import 'package:flutter/material.dart';
import 'package:flutter_pdfview/flutter_pdfview.dart';
import 'dart:io';
import 'package:path_provider/path_provider.dart';
import 'package:http/http.dart' as http;

class ImagePreviewScreen extends StatefulWidget {
  final String imagePath;

  ImagePreviewScreen({required this.imagePath});

  @override
  State<ImagePreviewScreen> createState() => _ImagePreviewScreenState();
}

class _ImagePreviewScreenState extends State<ImagePreviewScreen> {
  String extension = '';
  String? localPDFPath;
  bool isLoading = false;

  @override
  void initState() {
    super.initState();

    print("Hello"+ widget.imagePath);



    Uri uri = Uri.parse(widget.imagePath);
    String fileName = uri.pathSegments.last;
    extension = fileName.split('.').last.toLowerCase();

    print("File Extension: $extension");

    if (extension == "pdf") {
      loadPDF();
    }
  }

  Future<void> loadPDF() async {
    try {
      final response = await http.get(Uri.parse(widget.imagePath));
      final bytes = response.bodyBytes;

      final dir = await getTemporaryDirectory();
      final file = File('${dir.path}/temp.pdf');

      await file.writeAsBytes(bytes, flush: true);

      setState(() {
        localPDFPath = file.path;
        isLoading = false;
      });
    } catch (e) {
      print("Error loading PDF: $e");
      setState(() => isLoading = false);
    }
  }


  @override
  Widget build(BuildContext context) {
    Widget content;

    if (["jpg", "jpeg", "png"].contains(extension)) {
      content = Image.network(
        widget.imagePath,
        fit: BoxFit.contain,
        errorBuilder: (context, error, stackTrace) => Icon(Icons.broken_image),
      );
    } else if (extension == "pdf") {
      content = isLoading
          ? CircularProgressIndicator()
          : localPDFPath != null
          ? PDFView(filePath: localPDFPath!)
          : Text("Failed to load PDF.");
    } else if (extension == "docx") {
      content = Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(Icons.description, size: 80, color: Colors.blue),
          SizedBox(height: 16),
          Text("Word file preview not supported."),
          ElevatedButton(
            onPressed: () {
              // Launch in browser or download if needed
              ScaffoldMessenger.of(context).showSnackBar(
                  SnackBar(content: Text("Opening in browser...")));
            },
            child: Text("Open in Browser"),
          ),
        ],
      );
    } else {
      content = Text("Unsupported file format");
    }

    return Scaffold(
      appBar: AppBar(title: Text("Preview")),
      body: Center(child: content),
    );
  }
}
